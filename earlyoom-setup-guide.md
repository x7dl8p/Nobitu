# Earlyoom Desktop Notification Setup Guide

This guide explains how to configure `earlyoom` to automatically terminate memory-leaking processes and send a combined desktop notification displaying which process was killed and which process is next in line if memory pressure continues.

---

## Step 1: Install Earlyoom

Depending on your distribution, install `earlyoom`. On Debian/Ubuntu:

```bash
sudo apt update && sudo apt install -y earlyoom
```

---

## Step 2: Configure Systemd Service Privileges

To allow the notification script to run commands as the logged-in desktop user (required for `notify-send` and D-Bus access), systemd sandboxing must be relaxed.

1. Open the systemd unit file for editing:
   ```bash
   sudo systemctl edit --full earlyoom.service
   ```

2. Make the following changes in the editor:
   - Remove the `DynamicUser=true` line (or set it to `false`).
   - Remove the `ProtectHome=true` line (or change it to `false` / `read-only`).
   - Add `CAP_SETUID` and `CAP_SETGID` to `CapabilityBoundingSet` and `AmbientCapabilities`:
     ```ini
     CapabilityBoundingSet=CAP_KILL CAP_IPC_LOCK CAP_SETUID CAP_SETGID
     AmbientCapabilities=CAP_KILL CAP_IPC_LOCK CAP_SETUID CAP_SETGID
     ```
   - Remove or comment out any strict system call filters that block privilege elevation (like `SystemCallFilter=~@privileged` if present).

3. Save the file and reload systemd:
   ```bash
   sudo systemctl daemon-reload
   ```

---

## Step 3: Create the Notification Script

Create the notification script at `/usr/local/bin/earlyoom-notify.zsh` (or `.sh` depending on shell availability):

```bash
sudo tee /usr/local/bin/earlyoom-notify.zsh << 'EOF'
#!/bin/zsh

# Input variables from earlyoom:
# EARLYOOM_PID, EARLYOOM_NAME, EARLYOOM_CMDLINE, EARLYOOM_UID

# Replace with the target user's UID and Username
USER_ID=1000
USER_NAME="x7dl8p"
export DBUS_SESSION_BUS_ADDRESS="unix:path=/run/user/$USER_ID/bus"
export XDG_RUNTIME_DIR="/run/user/$USER_ID"

# Helper to find the app's icon name from its process name
get_app_icon() {
    local proc_name=$1
    local desktop_file=$(grep -l -r -E "Exec=.*$proc_name" /usr/share/applications /home/$USER_NAME/.local/share/applications 2>/dev/null | head -n 1)
    if [[ -n "$desktop_file" ]]; then
        local icon=$(grep "^Icon=" "$desktop_file" | cut -d= -f2 | head -n 1)
        if [[ -n "$icon" ]]; then
            echo "$icon"
            return
        fi
    fi
    echo "dialog-warning"
}

# 1. Identify the next process in line (largest non-ignored process)
IGNORE_REGEX="Xorg|gnome-shell|sshd|systemd-oomd"
process_list=$(ps -eo pid,rss,comm --no-headers | sort -k2 -rn)

next_pid=""
next_name=""

for line in ${(f)process_list}; do
    parts=(${=line})
    pid=$parts[1]
    comm=$parts[3]
    [[ -z "$pid" ]] && continue
    [[ "$pid" -eq "$EARLYOOM_PID" ]] && continue
    if [[ ! "$comm" =~ "$IGNORE_REGEX" ]]; then
        next_pid=$pid
        next_name=$comm
        break
    fi
done

# Prepare notification body
if [[ -n "$next_name" ]]; then
    BODY="$EARLYOOM_NAME ($EARLYOOM_PID) was killed, $next_name is next in line to be killed."
else
    BODY="$EARLYOOM_NAME ($EARLYOOM_PID) was killed."
fi

# Send single combined notification
TERMINATED_ICON=$(get_app_icon "$EARLYOOM_NAME")
sudo -u $USER_NAME DBUS_SESSION_BUS_ADDRESS=$DBUS_SESSION_BUS_ADDRESS XDG_RUNTIME_DIR=$XDG_RUNTIME_DIR \
    notify-send -i "$TERMINATED_ICON" -u normal -t 7000 \
    "Memory Reclaimed" \
    "$BODY"
EOF
```

Set executable permissions on the script:
```bash
sudo chmod +x /usr/local/bin/earlyoom-notify.zsh
```

---

## Step 4: Configure Earlyoom Arguments

Edit `/etc/default/earlyoom` to set the memory limits and ignore rules:

```bash
# Set available memory thresholds (SIGTERM at 10% free, SIGKILL at 5% free)
# Exclude critical OS services from being killed (--ignore)
# Sort candidates by RSS and call the notification script
EARLYOOM_ARGS="-m 10,5 -s 100 --ignore '(Xorg|gnome-shell|sshd|systemd-oomd)' --sort-by-rss -n -N /usr/local/bin/earlyoom-notify.zsh"
```

You can update it using:
```bash
echo 'EARLYOOM_ARGS="-m 10,5 -s 100 --ignore '\''(Xorg|gnome-shell|sshd|systemd-oomd)'\'' --sort-by-rss -n -N /usr/local/bin/earlyoom-notify.zsh"' | sudo tee /etc/default/earlyoom
```

---

## Step 5: Restart Service

Restart the daemon to apply all configuration changes:

```bash
sudo systemctl restart earlyoom
```

---

## Step 6: How to View System Logs

All logs are handled by systemd's journal. You can view them with:

```bash
journalctl -u earlyoom
```