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
 * 仅 OpenAPI 文档；获取上传视频token请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code UploadImagesController.getVideoUploadToken} merged(query/form + body，body 覆盖同名键) →
 * 仅读取 filename（String.valueOf trim 后空白 → null）；固定 videos 盘、group 恒 ""。
 * {@code FileStorageService.getUploadToken}：filename null → buildUploadKey 用 32 位无连字符 UUID；
 * 对象键 [projectName/]videos/{companyId}/{yyyy/MM/dd}/{md5(时间)}{filename|UUID}（不追加扩展名）。
 * 本端点无 COS 文件名扩展名校验（与 /upload_token 的 getPicUploadToken 不同）。
 * company_id 由 Operator JWT 注入（非请求字段）。双通道：同名 query/form 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierVideoUploadTokenBody",
		description = "获取上传视频token请求体（仅 filename 可选）")
public class EspierVideoUploadTokenBodyDoc {

	@Schema(
			description = "自定义文件名（可选；trim 后空白 → 服务端用 32 位无连字符 UUID；参与对象键基名，不追加扩展名；无扩展名校验）",
			example = "demo.mp4")
	public String filename;
}