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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；费率/入驻/商户分类枚举项，对应
 * {@code AdapayOpenAccountOtherCatService} 静态字典（{code,name} 两键）。
 */
@Schema(name = "AdapayOtherCatEntry", description = "枚举项（code + name）")
public class AdapayOtherCatEntryDoc {

	@Schema(description = "枚举编码", example = "01")
	public String code;

	@Schema(description = "枚举名称", example = "标准费率线上")
	public String name;
}