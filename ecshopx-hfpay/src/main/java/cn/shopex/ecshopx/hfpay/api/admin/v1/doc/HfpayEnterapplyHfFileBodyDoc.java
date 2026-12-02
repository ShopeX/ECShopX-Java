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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；汇付文件上传 multipart 请求体。
 * 证据：{@code HfpayEnterapplyController.hfFile}——@RequestPart("file") MultipartFile（required=false，但 null/空 →
 * 类级 Dingo badRequest=DINGO_422 包装 422「文件不能为空」）；@FlexibleBody Map + {@code HfpayHfFileRequestMergeService.merge}
 * （query/form 每键首值 + JSON body 非 null 键覆盖；multipart 时 trans_type/attach_type 走 form part 或 query）。
 * trans_type/attach_type trim 后必填（缺失 → 包装 422「缺少必填参数: trans_type」/「缺少必填参数: attach_type」）。
 * 校验顺序：先 loadForCompany（汇付天下参数未配置）再文件校验。
 * {@code HfpayHfFileFacadeService.upload} → {@code HfPayAcouFile01Client.file01}：文件扩展名取原文件名，
 * 上传名=当前 Unix 秒.ext；PKCS7 签名后 multipart POST 汇付 /api/alseFile/file01；无文件类型/大小校验。
 */
@Schema(name = "HfpayEnterapplyHfFileBody", description = "汇付文件上传 multipart 入参（file/trans_type/attach_type 必填）")
public class HfpayEnterapplyHfFileBodyDoc {

	@Schema(
			description = "附件类型（必填；form part/query/JSON body 合并，trim；缺失 → 包装 422「缺少必填参数: attach_type」；透传汇付 file01）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String attach_type;

	@Schema(
			description = "交易类型（必填；form part/query/JSON body 合并，trim；缺失 → 包装 422「缺少必填参数: trans_type」；透传汇付 file01）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String trans_type;

	@Schema(
			description = "上传文件（必填 file part；null/空 → 包装 422「文件不能为空」；扩展名取原文件名，无类型/大小校验；上传汇付时重命名为 当前Unix秒.ext）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			type = "string",
			format = "binary")
	public Object file;
}