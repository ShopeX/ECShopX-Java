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
 * 仅 OpenAPI 文档；定向促销日志成功信封（标准 ApiResult，getSpecificcrowddiscountLogList）。
 * data 恒 2 键：total_count（COUNT）+ list（12 键行）。**pageSize 缺省 -1 → 全量返回（≤0 不分页）**；>0 分页（page 生效）。
 * mobile 筛选查无会员 → {total_count:0,list:[]}。**activity_id 缺省（null）→ WHERE activity_id IS NULL**（非忽略）。
 * 只读（COUNT/SELECT + 会员/联系方式解密查询）；@DataPass 脱敏由 X-Datapass-Block 头/属性/query 驱动；GET 不触发 @ShopLog。
 * @Activated(routeAlias="specific.crowd.discount.loglist")。
 */
@Schema(name = "PromotionsSpecificCrowdDiscountLogSuccessEnvelope")
public class PromotionsSpecificCrowdDiscountLogSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public PromotionsSpecificCrowdDiscountLogDataDoc data;

	@Schema(name = "PromotionsSpecificCrowdDiscountLogData")
	public static class PromotionsSpecificCrowdDiscountLogDataDoc {

		@Schema(description = "总条数（COUNT；mobile 查无会员 → 0）", example = "1")
		public Long total_count;

		@Schema(description = "日志行数组（12 键；空 []）")
		public java.util.List<PromotionsSpecificCrowdDiscountLogRowDoc> list;
	}
}
