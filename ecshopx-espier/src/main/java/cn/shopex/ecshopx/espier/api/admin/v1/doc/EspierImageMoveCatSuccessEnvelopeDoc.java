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
 * 仅 OpenAPI 文档；移动图片到指定分类成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * UploadImagesController.moveImageCat:1006）。data 恒 1 键 status=true（boolean；全部图片已在目标分类时也幂等返回 true）。
 * 证据：{@code UploadImagesService.moveImageCat}（:574-684）：逐行 UPDATE image_cat_id + updated（仅未失效且分类不同的图片，固定前 100 条）。
 * @Activated(routeAlias="espier.image.move.cat")。
 */
@Schema(name = "EspierImageMoveCatSuccessEnvelope")
public class EspierImageMoveCatSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public EspierImageMoveCatDataDoc data;

	@Schema(name = "EspierImageMoveCatData")
	public static class EspierImageMoveCatDataDoc {

		@Schema(description = "操作是否成功（固定 true；全部已在目标分类也幂等 true）", example = "true")
		public Boolean status;
	}
}