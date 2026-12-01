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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取分类的子类成功信封（**标准 ApiResult**，{@code ApiResult.ok({total_count,list})}，
 * UploadImagesController.getCatChildren:496-504）。data 恒 2 键 total_count + list（分类行 12 键，复用添加/更新分类的行 schema）。
 * 证据：{@code UploadImagesService.getCatChildren}（:396-445）：selectCount + selectPage（**固定第 1 页 100 条**，created DESC）→
 * toImagesCatDataMap + parent_id null 归 0 + 多语言切片 mergeEspierUploadImagesCatImageCatNameForList；
 * 过滤 company_id + parent_id（applyParentIdFilter：缺失/空/"0" → 顶级 0；数字 BigDecimal 截断；非数字原样 SQL 匹配）+
 * supplier_id/merchant_id（JWT operator_type 决定）+ distributor_id（宽松解析）。
 * 副作用：只读查询 + 多语言读合并。@Activated(routeAlias="espier.image.cat.children")。
 */
@Schema(name = "EspierImageCatChildrenSuccessEnvelope")
public class EspierImageCatChildrenSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键 total_count + list）")
	public EspierImageCatChildrenDataDoc data;

	@Schema(name = "EspierImageCatChildrenData")
	public static class EspierImageCatChildrenDataDoc {

		@Schema(description = "子分类总数（selectCount；可能大于 list 长度——list 固定取前 100 条）", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = EspierImageCatEditSuccessEnvelopeDoc.EspierImageCatEditDataDoc.class),
				arraySchema = @Schema(description = "子分类行数组（12 键；created DESC，固定第 1 页 100 条；image_cat_name 含多语言切片；空则 []）"))
		public List<EspierImageCatEditSuccessEnvelopeDoc.EspierImageCatEditDataDoc> list;
	}
}