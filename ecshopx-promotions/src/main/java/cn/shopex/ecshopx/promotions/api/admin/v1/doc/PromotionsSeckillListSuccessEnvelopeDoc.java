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
 * 仅 OpenAPI 文档；秒杀列表成功信封（标准 ApiResult，SeckillActivityController.getSeckillActivityList）。
 * data 恒 2 键 total_count/list（行 35-36 键，无 items，见 PromotionsSeckillListRow）。
 * 白名单 11 query 经 getParameter 首值 trim；seckill_type 缺省 normal；seckill_id DESC；page/pageSize 宽松回退 1/20。
 * 副作用：无（只读 + 多语言/店铺 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="Promotions.seckill.list")。
 */
@Schema(name = "PromotionsSeckillListSuccessEnvelope")
public class PromotionsSeckillListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsSeckillListDataDoc data;

	@Schema(name = "PromotionsSeckillListData")
	public static class PromotionsSeckillListDataDoc {

		@Schema(description = "总条数（Long，同筛选 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "活动行数组（35-36 键，无 items；无数据 []）")
		public List<PromotionsSeckillListRowDoc> list;
	}
}