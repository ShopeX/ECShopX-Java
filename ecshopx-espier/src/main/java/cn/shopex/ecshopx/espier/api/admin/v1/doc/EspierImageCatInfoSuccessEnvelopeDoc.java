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

/**
 * 仅 OpenAPI 文档；获取分类详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * UploadImagesController.getCatInfo）。data 双形态：分类记录对象（12 键，复用添加/更新分类的行 schema）或空数组 []。
 * 证据：{@code UploadImagesService.getCatInfo}（:447-478）：path id 空白/含小数/非数字/溢出/行不存在 → []；
 * 命中 → toImagesCatDataMap（12 键）+ parent_id null 归 0 + 多语言切片 mergeEspierUploadImagesCatImageCatNameForList
 * （按 Accept-Language 覆盖 image_cat_name）。
 * 副作用：只读查询 + 多语言读合并。@Activated(routeAlias="espier.image.cat.info")。
 */
@Schema(name = "EspierImageCatInfoSuccessEnvelope")
public class EspierImageCatInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "分类详情：命中为分类记录对象（12 键，image_cat_name 含多语言切片）；id 空白/非整数/溢出/不存在为 []",
			oneOf = {
				EspierImageCatEditSuccessEnvelopeDoc.EspierImageCatEditDataDoc.class,
				EspierImageCatInfoEmptyArrayDoc.class
			})
	public Object data;
}