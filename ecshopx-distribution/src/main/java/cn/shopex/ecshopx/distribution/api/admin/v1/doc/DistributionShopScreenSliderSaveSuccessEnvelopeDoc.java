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
 * 仅 OpenAPI 文档；保存轮播成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ShopScreenController:771）。data 即保存后的轮播行（复用 DistributionShopScreenSliderGetRow，8 键；
 * style_params/image_list 输入为字符串时原样回显字符串）。
 * 副作用：按 company_id + distributor_id 新增或更新 distribution_shopscreen_slider 行。本方法无 @Activated。
 */
@Schema(name = "DistributionShopScreenSliderSaveSuccessEnvelope")
public class DistributionShopScreenSliderSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后的轮播行（8 键）")
	public DistributionShopScreenSliderGetRowDoc data;
}