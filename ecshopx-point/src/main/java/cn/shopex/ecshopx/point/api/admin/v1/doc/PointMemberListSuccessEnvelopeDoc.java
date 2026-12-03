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

package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；用户积分列表成功信封（**标准 ApiResult**，PointMemberController.lists:95）。
 * data 恒 2 键 total_count（Long）/list（PointMemberListService.lists:70-87）。
 * **行双分支异构（各恒 20 键）**：达摩 CRM 积分集成开启 → DM 行（PointMemberListDmRow，逐会员第三方分页合并，
 * total_count=Σ第三方 totalCount）；否则本地 point_member_log 行（PointMemberListLocalRow，created DESC）。
 * 过滤：company_id + 会员维度（mobile 精确/username 精确/name 模糊 → **user_id 集合交集**，交集空 → IN(0) 空结果；
 * 无维度过滤且 user_id>0 → 单会员）+ date_begin≠0 → created ≥ 值（**date_end 缺失 → 1=0 恒空**；有值 → ≤）。
 * page/pageSize 框架 int 绑定（缺省 1/20；非数字 → 框架 400）。
 * 副作用：DM 分支第三方 CRM 调用；本地只读；GET 不触发 @ShopLog。@Activated(routeAlias="point.member.list")。
 */
@Schema(name = "PointMemberListSuccessEnvelope")
public class PointMemberListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PointMemberListDataDoc data;

	@Schema(name = "PointMemberListData")
	public static class PointMemberListDataDoc {

		@Schema(description = "总条数（Long；本地 COUNT / DM Σ第三方 totalCount）", example = "1")
		public Long total_count;

		@io.swagger.v3.oas.annotations.media.ArraySchema(
				schema =
						@Schema(
								oneOf = {
									PointMemberListLocalRowDoc.class,
									PointMemberListDmRowDoc.class
								}),
				arraySchema =
						@Schema(description = "积分流水行数组（本地/DM 分支异构，各恒 20 键；无数据 []）"))
		public List<Object> list;
	}
}