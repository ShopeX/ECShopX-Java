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
 * 仅 OpenAPI 文档；解除并删除绑定银行卡请求（@FlexibleBody Map + query/form 首值合并后 body 非 null 键覆盖）。
 * 定位：company_id + card_num（+登录 user_id 可选等值 + 可选 distributor_id）selectOne；无卡 → result=false 不报错。
 * bind_card_id 非空 → 汇付 unbd01 解绑（第三方；resp_code 非 C00000/C00001/C00002 → 422 resp_desc 原文）；随后 DELETE hfpay_bank_card。
 */
@Schema(name = "HfpayBankdelBody", description = "解绑银行卡请求（2 键）")
public class HfpayBankdelBodyDoc {

	@Schema(description = "银行卡号（必填非空白 → 嵌入 400 缺少必填参数: card_num；trim 等值定位）", example = "6222020000000000000")
	public String card_num;

	@Schema(description = "店铺 id（可选；非空白须有效整数否则嵌入 400 distributor_id 格式错误，须为有效整数；等值过滤）", example = "0")
	public Object distributor_id;
}
