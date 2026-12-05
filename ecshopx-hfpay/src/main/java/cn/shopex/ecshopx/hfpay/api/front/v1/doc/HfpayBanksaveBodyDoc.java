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
 * 仅 OpenAPI 文档；保存提现银行卡请求（@FlexibleBody Map + query/form 首值合并后 body 非 null 键覆盖）。
 * 服务端强制覆写：company_id/user_id（JWT）、card_type=1、is_cash=1、user_cust_id（取入驻行，须已开通否则 422 您还未开通汇付天下商户号，无法进行银行卡绑定）。
 * 既有同卡行 bind_card_id 非空 → 422 请勿重复绑定；否则 **汇付 bind01 第三方绑卡**（resp_code C00000/A51003 且 bind_card_id 非空才成功；否则 422 resp_desc/绑卡失败）。
 * @Transactional：INSERT/UPDATE hfpay_bank_card 后回读 toDetailMap 13 键。
 */
@Schema(name = "HfpayBanksaveBody", description = "保存提现银行卡请求（4 键）")
public class HfpayBanksaveBodyDoc {

	@Schema(description = "银行卡号（必填非空白 → 422 银行卡号必填；trim；既有同卡已绑 → 422 请勿重复绑定）", example = "6222020000000000000")
	public String card_num;

	@Schema(description = "银行代号（card_type=0 对公必填 → 400/422 银行代号必填；本端点 card_type 恒 1 不触发）", example = "01020000")
	public String bank_id;

	@Schema(description = "银行名（可选；trim 空白→null 写库）", example = "工商银行")
	public String bank_name;

	@Schema(description = "店铺 id（可选；非空白须有效整数否则嵌入 400；空白→null）", example = "0")
	public Object distributor_id;
}
