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
 * 仅 OpenAPI 文档；添加/更新图片分类成功信封（**标准 ApiResult**，{@code ApiResult.ok(resultMap)}，
 * UploadImagesController.editImageCat:345-347）。data 为分类记录（12 键）。
 * 证据：{@code UploadImagesService.editImageCat}（:253-394）更新 updateById / 新建 insert →
 * {@code toImagesCatDataMap}（:686-701）逐键写入；类型来自 {@code UploadImagesCat} 域。
 * 新建 path = 父 path + 父 id + ","（顶级 ","）；distributor_id 新建固定 0。
 * 副作用：INSERT 或 UPDATE espier_uploadimages_cat。
 * @Activated(routeAlias="espier.image.cat.edit")。
 */
@Schema(name = "EspierImageCatEditSuccessEnvelope")
public class EspierImageCatEditSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分类记录（12 键）")
	public EspierImageCatEditDataDoc data;

	@Schema(name = "EspierImageCatEditData")
	public static class EspierImageCatEditDataDoc {

		@Schema(description = "分类主键 ID（自增）", example = "1")
		public Long image_cat_id;

		@Schema(description = "公司 ID（JWT 注入）", example = "1")
		public Long company_id;

		@Schema(description = "分类名称", example = "商品图")
		public String image_cat_name;

		@Schema(description = "父分类 ID（顶级 0）", example = "0")
		public Long parent_id;

		@Schema(description = "图片类型（如 item 商品；可空，未设置为 null）", example = "item")
		public String image_type;

		@Schema(description = "祖先路径（逗号包围，如 ,1,2,；顶级 ,）", example = ",")
		public String path;

		@Schema(description = "排序（缺省 0）", example = "1")
		public Long sort;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "供应商 ID（operator_type=supplier 时为 operator_id，否则 0）", example = "0")
		public Long supplier_id;

		@Schema(description = "店铺 ID（新建固定 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "商户 ID（operator_type=merchant 时为 JWT merchant_id，否则 0）", example = "0")
		public Long merchant_id;
	}
}