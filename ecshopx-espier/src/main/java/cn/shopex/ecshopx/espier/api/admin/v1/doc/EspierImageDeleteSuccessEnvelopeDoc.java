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
 * 仅 OpenAPI 文档；删除图片成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * UploadImagesController.deleteImage:992）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code UploadImagesService.deleteImage}（:544-572，@Transactional）：UPDATE espier_uploadimages SET disabled=true
 * （软删除，不物理删除、不删存储文件）WHERE company_id + image_id IN；0 行 → 422「未查询到更新数据」。
 * @Activated(routeAlias="espier.image.del")。
 */
@Schema(name = "EspierImageDeleteSuccessEnvelope")
public class EspierImageDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public EspierImageDeleteDataDoc data;

	@Schema(name = "EspierImageDeleteData")
	public static class EspierImageDeleteDataDoc {

		@Schema(description = "操作是否成功（固定 true；失败走嵌入 422 信封）", example = "true")
		public Boolean status;
	}
}