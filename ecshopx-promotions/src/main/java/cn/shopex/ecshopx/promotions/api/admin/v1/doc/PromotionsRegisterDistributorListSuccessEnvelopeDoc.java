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

import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAdminListRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；分销商列表（注册促销可选店铺）成功信封（标准 ApiResult，RegisterController.getDistributorList）。
 * data 恒 2 键 list（店铺行，复用 DistributionAdminListRow：distributor 全字段 + store_address/store_name/phone/rate + selfDeliveryRule）
 * /total_count（**Integer**，钳制 Integer.MAX）。
 * 过滤：company_id + is_valid=true + **排除已注册 register 促销的店铺**（distributor_promotions NOT IN；
 * query id 提供时排除该 promotion_id 的关联——编辑场景保留自身店铺）；created DESC；**固定第 1 页 100 条**（无分页参数）。
 * 副作用：无（只读 + 自配送 Redis lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.register.get")。
 */
@Schema(name = "PromotionsRegisterDistributorListSuccessEnvelope")
public class PromotionsRegisterDistributorListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsRegisterDistributorListDataDoc data;

	@Schema(name = "PromotionsRegisterDistributorListData")
	public static class PromotionsRegisterDistributorListDataDoc {

		@Schema(description = "店铺行数组（恒 81 固定键 + selfDeliveryRule，见 DistributionAdminListRow；固定前 100 条）")
		public List<DistributionAdminListRowDoc> list;

		@Schema(description = "总条数（**Integer**，排除已注册后的全量计数）", example = "1")
		public Integer total_count;
	}
}
