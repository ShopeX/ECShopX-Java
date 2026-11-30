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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code AdapayOpenAccountGenerateKeyService.generateKey}，data 固定两键）。
 * example 密钥为一次性生成的 1024 位演示密钥对（真实 DER/Base64 形态），仅用于文档展示，勿在任何环境使用。
 */
@Schema(name = "AdapayGenerateKeySuccessEnvelope")
public class AdapayGenerateKeySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "RSA 密钥对（1024 位）")
	public AdapayGenerateKeyDataDoc data;

	@Schema(name = "AdapayGenerateKeyData")
	public static class AdapayGenerateKeyDataDoc {

		@Schema(
				description =
						"私钥（PKCS#8 DER 的 Base64，无 PEM 头尾）。example 为一次性演示密钥，勿在任何环境使用",
				example =
						"MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAOja9kTZxcgJZCoVCfjOFu/MaVxkAg03glbkueIa6zO3Zmlg"
								+ "y8b9A2SgpSOrByM++9/QM3d8ovou8h9u5oUYtdT2wU4SFAbaRSo72fdN57ptbwNfeBwg6Y7lGw4gS/58h2xMCCAnXdB0kEmm"
								+ "rGMuoyhKcd6VD68Qcg/6sEed+9s3AgMBAAECgYAJmMSfj84b8W8kYNuZWn0NgwIwoZqICuqfRCv5Cpz4860P2MJtQA48vnYv"
								+ "4yOXK0hcMAt++C8LWpX1/68Wey87NJQ1YuaE3gGfCwkuGpNhXVO7wWnpyr0IIS7pMM6UiCdi6PlowHLkrof5pjOzVt3NbUoR"
								+ "AvltZJS4ck/rA/eiyQJBAPTkR0PLeEhfaZLRXRKHrBpFyOZ3hxDJZX6zzfyBlFuku8eUGaIIpJEoYPjr+aoj73yriF/2VuqJ"
								+ "MiLB7Fw4bisCQQDzaupESwsPh3EsMASAzYg9QfVE/+Y6OXr8JsPQyQ43o/B1oyguW8ssOq6P3OO6ytQLVbW90xPn6beMpDUq"
								+ "k00lAkEArzt1nxZGQIs9cRgs4CiCxt3ujrMyy5lA7fPdTnSuYxEyaPIZkW9byp65HQVFxjAmmu/nCrurn/GCFYrsBWU/twJA"
								+ "cZ0cfQW9wuDH3QUIhQnpphXsIemDDvgXRCvfx8qf/S5ipLWjooervBgjs/g4vs2+zQ+TRWeI6fz3dAiM3DNmlQJAAmomtp97"
								+ "8z0cBzQL2k7AUWxEntWFtTgHCjh6zrYddERQ2VFUN/q8Bm6BaWI0v9HC4cd+IyUPCOPiEdmfM0TNXg==")
		public String private_key;

		@Schema(
				description =
						"公钥（X.509 SubjectPublicKeyInfo DER 的 Base64，无 PEM 头尾）。example 为与私钥配对的一次性演示密钥",
				example =
						"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDo2vZE2cXICWQqFQn4zhbvzGlcZAINN4JW5LniGuszt2ZpYMvG/QNkoKUj"
								+ "qwcjPvvf0DN3fKL6LvIfbuaFGLXU9sFOEhQG2kUqO9n3Tee6bW8DX3gcIOmO5RsOIEv+fIdsTAggJ13QdJBJpqxjLqMoSnHe"
								+ "lQ+vEHIP+rBHnfvbNwIDAQAB")
		public String public_key;
	}
}