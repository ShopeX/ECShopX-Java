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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；拼团成员端点内嵌团行（PromotionGroupsTeamInfoService：company+team_id LIMIT 1，恒 13 键）。
 * 类型证据 PromotionGroupsTeam 域。**无 username 键**（与团列表行 14 键不同）；查无时外层 teamInfo 为空数组 []。
 */
@Schema(name = "PromotionsGroupsTeamBaseRow")
public class PromotionsGroupsTeamBaseRowDoc {

	@Schema(description = "自增 ID", example = "1")
	public Long id;

	@Schema(description = "团 ID 号（字符串）", example = "T202612100001")
	public String team_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "拼团活动 ID", example = "1")
	public Long act_id;

	@Schema(description = "团长会员 ID（可 null）", example = "2")
	public Long head_mid;

	@Schema(description = "开团时间（Unix 秒）", example = "1765296000")
	public Long begin_time;

	@Schema(description = "团结束时间（Unix 秒）", example = "1765382400")
	public Long end_time;

	@Schema(description = "参与人数", example = "2")
	public Long join_person_num;

	@Schema(description = "团状态：1 进行中 / 2 成功 / 3 失败", example = "1")
	public Long team_status;

	@Schema(description = "团购商品类型（缺省 services）", example = "normal")
	public String group_goods_type;

	@Schema(description = "是否禁用（可 null）", example = "false")
	public Boolean disabled;

	@Schema(description = "创建时间（Unix 秒）", example = "1765296000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1765296000")
	public Integer updated;
}