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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；子商户提现限额按会员覆盖行，对应
 * {@code AdapaySubMerchantDrawCashConfigService.getDrawCashConfig}（经 BsPaySubMerchantDrawCashConfigService 委托） draw_limit_list 元素（7 键）。
 */
@Schema(name = "BsPayDrawCashConfigLimitRow", description = "按会员覆盖的暂冻额度行（7 键）")
public class BsPayDrawCashConfigLimitRowDoc {

	@Schema(description = "会员主键（adapay_member.id）", example = "1")
	public Long id;

	@Schema(description = "会员主键（与 id 同值）", example = "1")
	public Long member_id;

	@Schema(description = "会员姓名（null → 空串）", example = "李四")
	public String user_name;

	@Schema(description = "商户名（person=会员姓名；corp=企业名称，null → 空串）", example = "示例科技有限公司")
	public String merchant_name;

	@Schema(description = "所在地（null → 空串）", example = "")
	public String location;

	@Schema(description = "联系人（person=会员姓名；corp=法人姓名，null → 空串）", example = "李四")
	public String contact_name;

	@Schema(description = "暂冻额度（元，两位小数字符串）", example = "100.00")
	public String draw_limit;
}