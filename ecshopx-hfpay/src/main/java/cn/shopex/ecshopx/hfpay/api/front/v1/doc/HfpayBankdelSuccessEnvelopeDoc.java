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
 * 仅 OpenAPI 文档；解绑银行卡成功信封（标准 ApiResult）。data 恒 {result:Boolean}。
 * 失败：嵌入 400（card_num 缺失/distributor_id 非整数）或嵌入 422（汇付 resp_desc/支付配置缺失）。副作用：汇付 unbd01 + DELETE hfpay_bank_card + Redis 日序号。类级 @FrontAuth。
 */
@Schema(name = "HfpayBankdelSuccessEnvelope")
public class HfpayBankdelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "解绑结果 data（恒 1 键）")
	public HfpayBankdelData data;

	@Schema(name = "HfpayBankdelData", description = "解绑结果")
	public static class HfpayBankdelData {

		@Schema(description = "是否删除成功（无匹配卡 false；DELETE 行数>0 true）", example = "true")
		public Boolean result;
	}
}
