package com.github.callrecorder.telecom;

import android.telecom.Call;
import android.telecom.InCallService;

import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.ui.callscreen.CallScreenNotifier;
import com.github.callrecorder.ui.callscreen.InCallActivity;
import com.github.callrecorder.util.LogStore;

public class NobituInCallService extends InCallService {

    @Override
    public void onCallAdded(Call call) {
        super.onCallAdded(call);
        CallManager.attach(this);
        CallManager.add(call);

        String number = numberOf(call);
        String name = ContactResolver.getContactName(this, number);
        LogStore.init(this);
        LogStore.append("InCallService bound for " + number + " state " + call.getState());

        if (call.getState() == Call.STATE_RINGING) {
            CallScreenNotifier.show(this, name, number, true);
        }
        startActivity(InCallActivity.intent(this, name, number));
    }

    @Override
    public void onCallRemoved(Call call) {
        super.onCallRemoved(call);
        CallManager.remove(call);
        if (!CallManager.hasCalls()) {
            LogStore.append("Last call removed, closing the call screen");
            CallScreenNotifier.cancel(this);
            CallManager.detach();
            InCallActivity.closeIfOpen();
        }
    }

    private static String numberOf(Call call) {
        if (call.getDetails() == null || call.getDetails().getHandle() == null) {
            return "";
        }
        return call.getDetails().getHandle().getSchemeSpecificPart();
    }
}
