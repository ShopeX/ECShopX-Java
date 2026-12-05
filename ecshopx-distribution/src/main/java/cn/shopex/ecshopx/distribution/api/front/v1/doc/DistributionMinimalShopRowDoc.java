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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；全部门店精简行（getAllDistributor，恒 4 键）。name/logo 语言表命中时被译文覆盖（overlayNameLogoFromOutsideLang）。
 */
@Schema(name = "DistributionMinimalShopRow")
public class DistributionMinimalShopRowDoc {

	@Schema(description = "店铺 id", example = "1")
	public Long distributor_id;

	@Schema(description = "店铺名称（语言覆盖）", example = "示例店铺")
	public String name;

	@Schema(description = "logo（语言覆盖，可 null）", nullable = true)
	public String logo;

	@Schema(description = "名称首字母", example = "S")
	public String first_letter;
}
