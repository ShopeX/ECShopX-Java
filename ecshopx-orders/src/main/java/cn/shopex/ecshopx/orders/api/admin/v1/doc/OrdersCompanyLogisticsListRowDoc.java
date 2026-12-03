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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；公司启用物流列表行（list 元素，**异构**：物流公司行 / 虚拟「其他」行）。
 * 证据：{@code CompanyLogisticsListService.getCompanyLogisticsList}（:93-114）物流公司行 13 键
 * （corp_id/corp_code/kuaidi_code/full_name/corp_name/order_sort/custom/created/updated/phone/logo/id/company_id）；
 * {@code CompanyRelLogisticsAdminListService.getCompanyLogisticsList}（:69-100）启用行追加 is_enable=true，
 * 并前插虚拟「其他」行（9 键：company_id/corp_code=OTHER/corp_id="0"/corp_name=其他/id="0"/is_enable=true/kuaidi_code=""/phone=""/logo=固定URL）。
 * **corp_id/id 多态**：物流公司行为 integer（id 未启用时 null），虚拟「其他」行为字符串 "0"。
 * full_name/order_sort/custom/created/updated 仅物流公司行有；is_enable 仅启用行（含其他）有，未启用行无此键。
 * company_id：启用行=本公司 int，未启用行=null，其他行=本公司 int。
 */
@Schema(name = "OrdersCompanyLogisticsListRow")
public class OrdersCompanyLogisticsListRowDoc {

	@Schema(description = "物流公司 ID（**多态**：物流公司行 integer；虚拟其他行字符串 \"0\"）", example = "1")
	public Object corp_id;

	@Schema(description = "快递鸟代码（其他行固定 OTHER）", example = "SF")
	public String corp_code;

	@Schema(description = "快递100代码（其他行空串）", example = "shunfeng")
	public String kuaidi_code;

	@Schema(description = "物流公司全名（仅物流公司行）", example = "顺丰速运")
	public String full_name;

	@Schema(description = "物流公司简称（其他行固定「其他」）", example = "顺丰")
	public String corp_name;

	@Schema(description = "排序（仅物流公司行，缺省 99）", example = "99")
	public Integer order_sort;

	@Schema(description = "是否自定义（仅物流公司行）", example = "false")
	public Boolean custom;

	@Schema(description = "创建时间（Unix 秒，仅物流公司行）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，nullable，仅物流公司行）", example = "1700000000")
	public Integer updated;

	@Schema(description = "物流公司电话（nullable；其他行空串）", example = "")
	public String phone;

	@Schema(description = "logo（nullable；其他行为固定 CDN URL）", example = "")
	public String logo;

	@Schema(description = "关联主键 ID（**多态**：物流公司行 integer，未启用 null；虚拟其他行字符串 \"0\"）", example = "1")
	public Object id;

	@Schema(description = "公司 ID（启用行=本公司 int；未启用行 null；其他行=本公司 int）", example = "1")
	public Integer company_id;

	@Schema(description = "是否启用（仅启用行含其他行=true；未启用行无此键）", example = "true")
	public Boolean is_enable;
}