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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信门店列表 data（恒 2 键 total_count/list）。过滤：本租户+未过期+is_open=true+distributor_id 精确；wxShopId DESC；**service 固定 ps=500（pageSize 仅校验 1..50 不参与实际分页）**。坐标分支行追加 distance 3 键并按 distance 升序重排。
 */
@Schema(name = "CompanysWxShopsListData")
public class CompanysWxShopsListDataDoc {

	@Schema(description = "过滤后总数", example = "1")
	public Long total_count;

	@Schema(description = "门店行数组（32 键 + 坐标分支 3 键；见 CompanysNearestWxShopRow）")
	public java.util.List<CompanysNearestWxShopRowDoc> list;
}
