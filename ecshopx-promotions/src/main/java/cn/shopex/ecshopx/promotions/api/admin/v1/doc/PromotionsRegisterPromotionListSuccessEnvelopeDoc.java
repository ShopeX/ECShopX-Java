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
 * 仅 OpenAPI 文档；注册促销列表成功信封（标准 ApiResult，RegisterController.getRegisterList）。
 * data 恒 2 键 total_count（Long）/list（行 8-9 键，见 PromotionsRegisterPromotionListRow）。
 * 仅 register_type=distributor；id ASC；DB 分页（page 缺省/最小 1；pageSize 缺省 10、钳制 1-200；空/0/非数字回退缺省）。
 * 副作用：无（只读 + 多语言/店铺格式化 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.register.get")。
 */
@Schema(name = "PromotionsRegisterPromotionListSuccessEnvelope")
public class PromotionsRegisterPromotionListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsRegisterPromotionListDataDoc data;

	@Schema(name = "PromotionsRegisterPromotionListData")
	public static class PromotionsRegisterPromotionListDataDoc {

		@Schema(description = "总条数（Long，distributor 类型全量计数）", example = "1")
		public Long total_count;

		@Schema(description = "注册促销行数组（8-9 键；无数据 []）")
		public List<PromotionsRegisterPromotionListRowDoc> list;
	}
}