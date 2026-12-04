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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长提现列表行（恒 16 键；**mobile 解密明文透出**；created_date=created yyyy-MM-dd HH:mm:ss〔null 按 0〕）。
 */
@Schema(name = "CommunityWithdrawalListRow")
public class CommunityWithdrawalListRowDoc {

	@Schema(description = "提现单 id", example = "1")
	public Long id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "店铺 id（缺省 0）", example = "0")
	public Integer distributor_id;

	@Schema(description = "团长 id", example = "10")
	public Long chief_id;

	@Schema(description = "收款账号（DB 原值）", nullable = true)
	public String pay_account;

	@Schema(description = "收款人姓名", nullable = true)
	public String account_name;

	@Schema(description = "银行名", nullable = true)
	public String bank_name;

	@Schema(description = "手机号（**解密明文**；null → null）", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "提现金额（分）", example = "100")
	public Integer money;

	@Schema(description = "状态（apply 待处理/reject 拒绝/success 提现成功/process 处理中/failed 提现失败）", example = "apply")
	public String status;

	@Schema(description = "备注", nullable = true)
	public String remarks;

	@Schema(description = "支付方式", nullable = true)
	public String pay_type;

	@Schema(description = "微信小程序 appid", nullable = true)
	public String wxa_appid;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Integer created;

	@Schema(description = "更新时间秒", nullable = true)
	public Integer updated;

	@Schema(description = "创建时间文本（yyyy-MM-dd HH:mm:ss；null 按 0 → 1970）", example = "2026-01-01 00:00:00")
	public String created_date;
}
