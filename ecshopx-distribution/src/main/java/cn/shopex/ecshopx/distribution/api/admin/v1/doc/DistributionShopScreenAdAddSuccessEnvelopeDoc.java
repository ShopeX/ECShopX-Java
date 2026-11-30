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
 * 仅 OpenAPI 文档；添加广告成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ShopScreenController:157）。data 即新增广告行（复用 DistributionShopScreenAdListRow，11 键；
 * AdvertisementColumnNamesDataMapper.toColumnNamesData）。
 * 副作用：插入 distribution_shopscreen_advertisement 行；DataIntegrityViolation → 422「保存失败」。本方法无 @Activated。
 */
@Schema(name = "DistributionShopScreenAdAddSuccessEnvelope")
public class DistributionShopScreenAdAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新增广告行（11 键）")
	public DistributionShopScreenAdListRowDoc data;
}