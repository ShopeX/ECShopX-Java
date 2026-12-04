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
 * 仅 OpenAPI 文档；管理员管理的门店数据成功信封（**非 ApiResult：控制器直接返回 {"data":body}，无 code/msg 键**）。
 * data 恒 2 键 total_count（COUNT）+ list（10 键行）。**salesperson_id 缺失/非正整数 → {total_count:0,list:[]} 不报错**。
 * store_type 空白 → shop；store_name 模糊先查 distributor 名转 ID IN（无命中 → IN(0) 空结果）。
 * pageSize ≤0 → 全量；page ＜1 → 1。只读（含 Redis 公司 logo 读取）；GET 不触发 @ShopLog。
 * **@Activated 复用 shop.salesperson.update 别名（源码如此）**。
 */
@Schema(name = "SalespersonRelShopListSuccessEnvelope")
public class SalespersonRelShopListSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 2 键）")
	public SalespersonRelShopListDataDoc data;

	@Schema(name = "SalespersonRelShopListData")
	public static class SalespersonRelShopListDataDoc {

		@Schema(description = "总条数（COUNT；id 无效 → 0）", example = "1")
		public Long total_count;

		@Schema(description = "门店行数组（10 键；空 []）")
		public java.util.List<SalespersonRelShopListRowDoc> list;
	}
}
