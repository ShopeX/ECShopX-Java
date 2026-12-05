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

package cn.shopex.ecshopx.hfpay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取多条银行卡信息成功信封（标准 ApiResult，**data 为行数组**；无匹配 → []）。
 * listBankCardsAsMaps：company（+登录 user_id 可选）等值；distributor_id 非空白非数字 → **1=0 空结果不报错**（区别 bankinfo 的 400）；updated_at DESC,id DESC 全量。
 * 行复用 HfpayFrontBankCardRow（toDetailMap 13 键）。只读。
 */
@Schema(name = "HfpayBanklistSuccessEnvelope")
public class HfpayBanklistSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(implementation = HfpayFrontBankCardRowDoc.class))
	public java.util.List<Object> data;
}
