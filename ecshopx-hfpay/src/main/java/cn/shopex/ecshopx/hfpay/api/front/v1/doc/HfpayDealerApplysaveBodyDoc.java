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
 * 仅 OpenAPI 文档；保存经销员入驻信息请求体（@FlexibleBody Map；**仅 body，无 query 合并**）。
 * 控制器强制覆写：company_id/user_id（JWT）、apply_type=3、id_card_type=10（证件类型必填校验恒过）。
 * 其余可传键=applyColumnData 白名单（hfpay_enterapply 列 snake 键，null 值忽略）：bank_acct_name/bank_id/bank_name/bank_prov/bank_area/bank_branch/occupation 等；白名单外键忽略。
 * 既有申请 status=2/3 → 422 请勿重复申请；user_cust_id 空/0 → 汇付 user01 开户（第三方副作用），resp_code C00000→status 3+C00001/C00002→status 2，其余 → 422 resp_desc 原文。
 */
@Schema(name = "HfpayDealerApplysaveBody", description = "经销员入驻保存请求（4 必填键 + 72 列白名单可选键）")
public class HfpayDealerApplysaveBodyDoc {

	@Schema(description = "用户姓名（必填非空白 → 422 用户姓名必填；trim 后送汇付 user01）", example = "张三")
	public String user_name;

	@Schema(description = "身份证号（必填非空白 → 422 身份证号必填）", example = "310101199001011234")
	public String id_card;

	@Schema(description = "手机号（必填非空白 → 422 手机号必填）", example = "13800000000")
	public String user_mobile;

	@Schema(description = "银行卡号（必填非空白 → 422 银行卡号必填）", example = "6222020000000000000")
	public String bank_acct_num;
}
