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
 * 仅 OpenAPI 文档；获取最近门店成功响应（**非标准 ApiResult：仅 {data:...}**）。
 * **data 多态**：无坐标（lat/lng 均缺失/空/0）→ 数组（未过期 is_default 优先 LIMIT 1，无则任意未过期 LIMIT 1；无 → []）；坐标分支（任一非空非 0）→ **单个最近行对象**（未过期前 500 按 wxShopId DESC，平面距离最小；无 → []）。类级 @FrontNoAuth（security=[]）。只读。
 */
@Schema(name = "CompanysNearestWxShopsSuccessEnvelope")
public class CompanysNearestWxShopsSuccessEnvelopeDoc {

	@Schema(description = "门店行数组（无坐标分支）或单个最近行（坐标分支）或 []；见 CompanysNearestWxShopRow", example = "[]")
	public Object data;
}
