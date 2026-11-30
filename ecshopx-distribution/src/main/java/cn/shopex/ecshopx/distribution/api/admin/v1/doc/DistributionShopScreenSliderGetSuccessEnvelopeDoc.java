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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；轮播图成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ShopScreenController:824）。data 即轮播图数据行（DistributionShopScreenSliderGetRow，8 键；无记录时默认载荷 7 键）。
 * 只读查询。本方法无 @Activated。
 */
@Schema(name = "DistributionShopScreenSliderGetSuccessEnvelope")
public class DistributionShopScreenSliderGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "轮播图数据行（8 键，slide_id 条件出现）")
	public DistributionShopScreenSliderGetRowDoc data;
}