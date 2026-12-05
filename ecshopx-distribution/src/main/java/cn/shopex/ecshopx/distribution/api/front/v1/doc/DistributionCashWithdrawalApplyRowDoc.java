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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；佣金提现单行（CashWithdrawalApplyService.buildRowMap:162-179，恒 14 键 snake_case；remarks 恒 null）。证据：CashWithdrawal 域字段类型（id/company_id/shop_id/created/updated Long；money Integer；其余 String）。
 */
@Schema(name = "DistributionCashWithdrawalApplyRow")
public class DistributionCashWithdrawalApplyRowDoc {

	@Schema(description = "提现单 id（自增）", example = "1")
	public Long id;

	@Schema(description = "企业 id", example = "11")
	public Long company_id;

	@Schema(description = "分销商 id（字符串，默认店/总店）", example = "1")
	public String distributor_id;

	@Schema(description = "门店 id（缺省 0）", example = "0")
	public Long shop_id;

	@Schema(description = "分销商名称", example = "示例店铺")
	public String distributor_name;

	@Schema(description = "申请人 open_id（claims，可为空串）", example = "open-1")
	public String open_id;

	@Schema(description = "申请人会员 id（claims，可为空串）", example = "101")
	public String user_id;

	@Schema(description = "分销商手机号（店铺信息原样）", example = "13800138000")
	public String distributor_mobile;

	@Schema(description = "提现金额（分，Integer）", example = "100")
	public Integer money;

	@Schema(description = "提现状态（新建恒 apply）", example = "apply")
	public String status;

	@Schema(description = "备注（新建恒 null）（恒 null）", nullable = true)
	public String remarks;

	@Schema(description = "小程序 appid（claims.wxapp_appid，可为空串）", example = "wx1234567890abcdef")
	public String wxa_appid;

	@Schema(description = "创建时间（秒）", example = "1767225600")
	public Long created;

	@Schema(description = "更新时间（秒）", example = "1767225600")
	public Long updated;
}
