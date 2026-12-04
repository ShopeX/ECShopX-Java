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


package cn.shopex.ecshopx.ali.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付宝小程序码成功信封（标准 ApiResult）。
 * 副作用：Redis 写入 {company_id原始串}_{uuid32} → 推广参数 JSON（TTL 30 天）；scene=share_id={uuid}；调支付宝 alipay.open.app.qrcode.create。
 * @FrontNoAuth 公开面（security=[]）；类级 DINGO_FIXED（Resource/BadRequest 均嵌入固定 422）。
 */
@Schema(name = "AliQrcodeSuccessEnvelope")
public class AliQrcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public AliQrcodeDataDoc data;
}
