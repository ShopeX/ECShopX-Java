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
 * 仅 OpenAPI 文档；删除满减满折成功信封（**标准 ApiResult**，MarketingActivityController.deleteMarketingActivity）。
 * data 恒 1 键 status，**双形态**：提前结束分支 → Boolean（true 成功 / false 更新 0 行回滚仍 200）；
 * 物理删除分支 → 删除前活动快照对象（恒 40 键，见 PromotionsMarketingDeleteSnapshotRow，仅 waiting 可删）。
 * 副作用（@Transactional）：物理删除 DELETE 活动/活动商品/赠品/促销标签四表；提前结束 UPDATE end_time=now（活动+商品）+删标签；
 * 两分支 afterCommit 均发导购上架 Job + 活动事件；@ShopLog 非 GET 操作员日志（尽力而为）。
 * @Activated(routeAlias="marketing.delete")。
 */
@Schema(name = "PromotionsMarketingDeleteSuccessEnvelope")
public class PromotionsMarketingDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsMarketingDeleteDataDoc data;

	@Schema(name = "PromotionsMarketingDeleteData")
	public static class PromotionsMarketingDeleteDataDoc {

		@Schema(description = "提前结束分支为 Boolean；物理删除分支为活动快照对象（恒 40 键，见 PromotionsMarketingDeleteSnapshotRow）",
				oneOf = {PromotionsMarketingDeleteSnapshotRowDoc.class})
		public Object status;
	}
}
