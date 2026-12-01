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
 * 仅 OpenAPI 文档；删除图片分类成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * UploadImagesController.delImgCat:525-528）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code UploadImagesService.delImgCat}（:494-542，@Transactional）：有子分类 → 422「请先删除子文件夹」；
 * 分类下存在未失效图片 → 422「该文件夹下存在图片，不能删除」；行不存在/删除 0 行 → 422「删除的数据不存在」；
 * 删除多语言切片（按配置语言列表）+ DELETE espier_uploadimages_cat 行。
 * @Activated(routeAlias="espier.image.cat.del")。
 */
@Schema(name = "EspierImageCatDeleteSuccessEnvelope")
public class EspierImageCatDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public EspierImageCatDeleteDataDoc data;

	@Schema(name = "EspierImageCatDeleteData")
	public static class EspierImageCatDeleteDataDoc {

		@Schema(description = "操作是否成功（固定 true；失败走嵌入 422 信封）", example = "true")
		public Boolean status;
	}
}