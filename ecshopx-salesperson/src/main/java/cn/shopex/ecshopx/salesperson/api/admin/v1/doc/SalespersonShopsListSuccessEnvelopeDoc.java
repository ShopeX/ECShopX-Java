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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取所有门店人员列表成功信封（**非 ApiResult：控制器直接返回 {"data":body}，无 code/msg 键**）。
 * data 恒 3 键：total_count + list（32 键行）+ **datapass_block（0/1 回显）**。
 * shop_id/distributor_id 请求优先，缺省回退 JWT shop_ids/distributor_ids；distributor 绑定命中空 → 整体空。
 * page 非数字/＜1 → 1；pageSize 缺省/非数字 → 20，**≤0 → 全量**。
 * **@DataPass：X-Datapass-Block truthy → name（maskTruename）/mobile（maskMobile）掩码**。只读；GET 不触发 @ShopLog。
 * @Activated(routeAlias="shop.salesperson.lists")。
 */
@Schema(name = "SalespersonShopsListSuccessEnvelope")
public class SalespersonShopsListSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 3 键）")
	public SalespersonShopsListDataDoc data;

	@Schema(name = "SalespersonShopsListData")
	public static class SalespersonShopsListDataDoc {

		@Schema(description = "总条数（COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "人员行数组（32 键；空 []）")
		public java.util.List<SalespersonShopsListRowDoc> list;

		@Schema(description = "脱敏开关回显（0/1）", example = "0")
		public Integer datapass_block;
	}
}
