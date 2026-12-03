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
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员签到活动列表成功信封（标准 ApiResult，MemberSignInController.listActivities）。
 * data 恒 4 键 **list（前）/total_count/page/page_size（回显解析值）**；行恒 7 键（无 tiers）。
 * name LIKE 模糊（%/_/\\ 转义）；id DESC；DB 分页（page 缺省/最小 1；page_size 缺省 20、**钳制 1-100**，非数字回退缺省）。
 * 副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.member_signin.activities.list")。
 */
@Schema(name = "PromotionsMemberSigninActivityListSuccessEnvelope")
public class PromotionsMemberSigninActivityListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 4 键，list 在前）")
	public PromotionsMemberSigninActivityListDataDoc data;

	@Schema(name = "PromotionsMemberSigninActivityListData")
	public static class PromotionsMemberSigninActivityListDataDoc {

		@Schema(description = "活动行数组（恒 7 键，无 tiers；无数据 []）")
		public List<PromotionsMemberSigninActivityListRowDoc> list;

		@Schema(description = "总条数（Long，同筛选条件 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "页码回显（解析后 ≥1）", example = "1")
		public Integer page;

		@Schema(description = "每页条数回显（解析后 1-100，缺省 20）", example = "20")
		public Integer page_size;
	}
}