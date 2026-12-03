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

package cn.shopex.ecshopx.payment.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；生成RSA密钥成功信封（**标准 ApiResult**，PaymentController.genRsaKey:143）。
 * data 恒 2 键 rsa_private_key/rsa_public_key（PaymentRsaKeyGenerateService.genRsaKey:31-62）：
 * **每次新生成 RSA 1024 密钥对**，PKCS#8 私钥/X.509 公钥 DER 字节 Base64 编码（无 PEM 头尾/换行）。
 * 生成/编码失败 → Resource「密钥生成失败」→ HTTP 200 嵌入 422（GlobalExceptionHandler DINGO）。
 * 副作用：**无持久化**（仅内存生成，不落 Redis/DB）；GET 不触发 @ShopLog。@Activated(routeAlias="trade.payment.rsa.gen")。
 */
@Schema(name = "PaymentRsaKeySuccessEnvelope")
public class PaymentRsaKeySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "RSA 密钥对（恒 2 键）")
	public PaymentRsaKeyDataDoc data;

	@Schema(name = "PaymentRsaKeyData")
	public static class PaymentRsaKeyDataDoc {

		@Schema(description = "RSA 1024 私钥（PKCS#8 DER Base64，无 PEM 头尾；每次新生成，不持久化）",
				example = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBA...")
		public String rsa_private_key;

		@Schema(description = "RSA 1024 公钥（X.509 DER Base64，无 PEM 头尾）",
				example = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQD...")
		public String rsa_public_key;
	}
}