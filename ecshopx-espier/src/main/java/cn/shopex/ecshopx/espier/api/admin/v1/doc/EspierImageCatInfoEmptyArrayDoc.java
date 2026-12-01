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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；获取分类详情 data 的空数组形态（{@code Collections.emptyList()}）。
 * 证据：{@code UploadImagesService.getCatInfo}（:447-468）：path id 空白 / 含小数 / 非数字 / 溢出 / 行不存在 → 返回 []。
 */
@Schema(
		name = "EspierImageCatInfoEmptyArray",
		description = "空数组 []（id 空白/非整数/溢出/分类不存在时 data 为此形态）",
		type = "array")
public class EspierImageCatInfoEmptyArrayDoc extends ArrayList<Object> {

	private static final long serialVersionUID = 1L;
}