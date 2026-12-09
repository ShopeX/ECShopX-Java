/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.common.dispatch;

import java.util.Optional;

/**
 * Short-lived one-time store for merchant SMS password notices.
 * Dispatch payloads carry only the opaque token, never the plaintext password.
 */
public interface MerchantPasswordNoticeCredentialStore {

	/** Stores {@code plainPassword} and returns a one-time token. */
	String store(String plainPassword);

	/** Consumes the token exactly once; empty if missing, already used, or expired. */
	Optional<String> consume(String token);
}
