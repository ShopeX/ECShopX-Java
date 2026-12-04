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
 * 仅 OpenAPI 文档；签到记录成功信封（**非 ApiResult：控制器直接返回 {"data":body}，无 code/msg 键**）。
 * data 恒 2 键 total_count + list（10 键行，created DESC,id DESC）。
 * name/mobile 筛选先查 shopping_guide（非 delete）转 ID IN（mobile 加密精确 eq；name 对加密列 like 通常不命中）；无命中 → 空。
 * **distributor_id 有值但店铺简表全查无 → 整体空 {total_count:0,list:[]}**。只读；GET 不触发 @ShopLog。
 * @Activated(routeAlias="shop.salesperson.signlogs")。
 */
@Schema(name = "SalespersonSignlogsSuccessEnvelope")
public class SalespersonSignlogsSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 2 键）")
	public SalespersonSignlogsDataDoc data;

	@Schema(name = "SalespersonSignlogsData")
	public static class SalespersonSignlogsDataDoc {

		@Schema(description = "总条数（COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "签到行数组（10 键；空 []）")
		public java.util.List<SalespersonSignlogsRowDoc> list;
	}
}
