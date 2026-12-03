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
 * 仅 OpenAPI 文档；拼团团行（PromotionGroupsTeamListService.teamRowWithoutUsername 恒 13 键 + enrichUsername 追加 username，共 14 键）。
 * 类型证据 PromotionGroupsTeam 域。username=团长 members_info.username 解密值（空白回退 members.mobile 解密值；查无 ""；head_mid null → ""）；**不掩码**。
 */
@Schema(name = "PromotionsGroupsTeamRow")
public class PromotionsGroupsTeamRowDoc {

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

	@Schema(description = "团结束时间（Unix 秒；按成团时效与活动结束时间计算）", example = "1765382400")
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

	@Schema(description = "团长用户名（members_info.username 解密；空白回退 members.mobile 解密；查无/head_mid null → \"\"；不掩码）", example = "13800138000")
	public String username;
}