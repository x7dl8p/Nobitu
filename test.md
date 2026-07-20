# Feature Request: Automatic Port Forwarding in Remote SSH Mode

I am really enjoying using Zed for remote development. The editor is incredibly fast, and the Remote SSH experience is already very smooth.

One quality-of-life feature that would make remote development even better is automatic port forwarding. Currently, when starting a dev server (like a Next.js app on port 3000) inside a container or VM, it is not accessible on the host machine's localhost. Developers have to manually configure SSH tunnels or find and use the container's IP to test my work, and due to certain conditions ip is chnaging for me.

In editors like VS Code, port forwarding happens automatically in the background. As soon as a port begins listening on the remote side, the IDE forwards it to localhost on the host machine.

Adding automatic port forwarding to Zed would make developing in containers, VMs, and remote environments feel completely seamless.

Thank you to the team for building such a great editor!