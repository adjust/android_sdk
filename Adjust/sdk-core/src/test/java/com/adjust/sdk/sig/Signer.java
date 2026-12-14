package com.adjust.sdk.sig;

/**
 * Stand-in for the signature library, which AdjustInstance.initSdk requires and finds by
 * reflection. Only lets unit tests start the SDK; it signs nothing.
 */
public class Signer {
    public Signer() {}
}
