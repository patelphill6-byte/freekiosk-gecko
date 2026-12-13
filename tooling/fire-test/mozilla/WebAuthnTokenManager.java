/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/. */
package org.mozilla.geckoview;
import java.nio.ByteBuffer;
import org.mozilla.gecko.annotation.WrapForJNI;
import org.mozilla.gecko.util.GeckoBundle;
import org.mozilla.gecko.util.WebAuthnUtils;
/** Local verification only: unavailable passkeys, retains the native interface. */
class WebAuthnTokenManager {
  @WrapForJNI(calledFrom = "gecko")
  private static GeckoResult<WebAuthnUtils.MakeCredentialResponse> webAuthnMakeCredential(
      GeckoBundle credentialBundle, ByteBuffer userId, ByteBuffer challenge, Object[] idList,
      ByteBuffer transportList, GeckoBundle authenticatorSelection, GeckoBundle extensions,
      int[] algs, ByteBuffer clientDataHash, String requestJSON) {
    return GeckoResult.fromException(new WebAuthnUtils.Exception("NOT_SUPPORTED_ERR"));
  }
  @WrapForJNI(calledFrom = "gecko")
  private static GeckoResult<WebAuthnUtils.GetAssertionResponse> webAuthnGetAssertion(
      ByteBuffer challenge, Object[] idList, ByteBuffer transportList, GeckoBundle assertionBundle,
      GeckoBundle extensions, ByteBuffer clientDataHash, String requestJSON) {
    return GeckoResult.fromException(new WebAuthnUtils.Exception("NOT_SUPPORTED_ERR"));
  }
  @WrapForJNI(calledFrom = "gecko")
  private static GeckoResult<Boolean> webAuthnIsUserVerifyingPlatformAuthenticatorAvailable() {
    return GeckoResult.fromValue(false);
  }
}
