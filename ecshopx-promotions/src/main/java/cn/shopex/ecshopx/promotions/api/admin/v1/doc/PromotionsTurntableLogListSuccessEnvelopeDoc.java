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
 * 仅 OpenAPI 文档；大转盘日志成功信封（标准 ApiResult，TurntableController.getLogStatistics）。
 * data 恒 2 键 total_count（Long）/list（行 8 键基础 + 条件 user_card_code/mobile）。
 * **仅 status IN (SUCCESS, GRANT_FAILED)**（不含 PROCESSING/COST_FAILED，与 COUNT/C 端/导出统一口径）；
 * id ASC，DB 分页（page 缺省 1 最小 1；page_size 缺省 20 最小 1，非数字回退缺省）。
 * 副作用：无（只读 + 会员摘要 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.turntable.log.list.get")。
 */
@Schema(name = "PromotionsTurntableLogListSuccessEnvelope")
public class PromotionsTurntableLogListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsTurntableLogListDataDoc data;

	@Schema(name = "PromotionsTurntableLogListData")
	public static class PromotionsTurntableLogListDataDoc {

		@Schema(description = "总条数（Long，SUCCESS/GRANT_FAILED 口径）", example = "1")
		public Long total_count;

		@Schema(description = "日志行数组（8 键基础 + 条件会员卡号/手机号；无数据 []）")
		public List<PromotionsTurntableLogRowDoc> list;
	}
}
