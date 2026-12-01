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
 * 仅 OpenAPI 文档；获取图片列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({total_count,list})}，
 * UploadImagesController.getImageList:977-979）。data 恒 2 键 total_count + list（图片行 16 键）。
 * 证据：{@code UploadImagesService.getImageList}（:182-251）：selectCount + LIMIT/OFFSET（created DESC, image_id DESC）→
 * toImageListRowMap；过滤 company_id + supplier_id/merchant_id（JWT operator_type 决定）+ distributor_id +
 * disabled（truthy → 仅失效行，否则仅未失效）+ storage（缺省 image）+ image_name（truthy 时精确匹配）+ image_cat_id（可选）。
 * pageSize=0 → list=[]（total_count 仍计数）。
 * 副作用：只读分页查询。@Activated(routeAlias="espier.image.list")。
 */
@Schema(name = "EspierImageListSuccessEnvelope")
public class EspierImageListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键 total_count + list）")
	public EspierImageListDataDoc data;

	@Schema(name = "EspierImageListData")
	public static class EspierImageListDataDoc {

		@Schema(description = "图片总数（selectCount）", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = EspierImageListRowDoc.class),
				arraySchema = @Schema(description = "图片行数组（16 键；created DESC, image_id DESC；pageSize=0 或无数据 → []）"))
		public List<EspierImageListRowDoc> list;
	}
}