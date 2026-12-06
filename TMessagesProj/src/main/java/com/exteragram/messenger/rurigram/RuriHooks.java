package com.exteragram.messenger.rurigram;

import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;

public final class RuriHooks {
    public static TLObject filterOutgoingRequest(int currentAccount, TLObject object) {
        if (object == null) {
            return null;
        }
        RuriConfig.ensureLoaded();
        if (!RuriConfig.ghostModeEnabled) {
            return object;
        }
        if (RuriConfig.ghostDontSendRead) {
            if (object instanceof TLRPC.TL_messages_readHistory
                    || object instanceof TLRPC.TL_channels_readHistory
                    || object instanceof TLRPC.TL_messages_readEncryptedHistory
                    || object instanceof TLRPC.TL_messages_readMessageContents) {
                return null;
            }
        }
        if (RuriConfig.ghostDontSendTyping) {
            if (object instanceof TLRPC.TL_messages_setTyping
                    || object instanceof TLRPC.TL_messages_setEncryptedTyping) {
                return null;
            }
        }
        if (RuriConfig.ghostAlwaysOffline) {
            if (object instanceof TL_account.updateStatus) {
                ((TL_account.updateStatus) object).offline = true;
            }
        }
        return object;
    }
}
