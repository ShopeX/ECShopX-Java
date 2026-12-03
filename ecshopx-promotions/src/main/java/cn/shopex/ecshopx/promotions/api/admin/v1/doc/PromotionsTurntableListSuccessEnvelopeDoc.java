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
 * 仅 OpenAPI 文档；大转盘列表成功信封（标准 ApiResult，TurntableController.getDrawActivityList → TurntableActivityListService.getDrawActivityList）。
 * data 恒 2 键 total_count（Long，同筛选条件 selectCount）/list（行恒 16 键，见 PromotionsTurntableListRow）。
 * **本端点无业务 422**：activity_id 非数字仅忽略该筛选；page/pageSize 非法回退缺省（1/10，最小 1）；status 非枚举值忽略筛选。
 * 排序：无 status → 进行中→未开始→已结束，组内 created DESC；有 status（notstart/expire/online）→ 仅 created DESC。
 * 副作用：无（只读 + 多语言 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.turntable.list.get")。
 */
@Schema(name = "PromotionsTurntableListSuccessEnvelope")
public class PromotionsTurntableListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsTurntableListDataDoc data;

	@Schema(name = "PromotionsTurntableListData")
	public static class PromotionsTurntableListDataDoc {

		@Schema(description = "总条数（Long，同筛选条件的 selectCount，不受分页影响）", example = "1")
		public Long total_count;

		@Schema(description = "活动行数组（恒 16 键；无数据 []）")
		public List<PromotionsTurntableListRowDoc> list;
	}
}