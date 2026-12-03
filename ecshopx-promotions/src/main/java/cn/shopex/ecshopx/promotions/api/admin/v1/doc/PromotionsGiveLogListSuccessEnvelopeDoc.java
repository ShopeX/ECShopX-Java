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
 * 仅 OpenAPI 文档；发券日志成功信封（标准 ApiResult，GivePromotionsController.getGiveLog）。
 * data 恒 2 键 total_count（Long）/list（行恒 7 键）。
 * 过滤 company_id + **JWT distributor_id ≠0 时限定店铺**；created DESC，DB 分页。
 * 副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.give.list")。
 */
@Schema(name = "PromotionsGiveLogListSuccessEnvelope")
public class PromotionsGiveLogListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsGiveLogListDataDoc data;

	@Schema(name = "PromotionsGiveLogListData")
	public static class PromotionsGiveLogListDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "发券日志行数组（恒 7 键；无数据 []）")
		public List<PromotionsGiveLogRowDoc> list;
	}
}
