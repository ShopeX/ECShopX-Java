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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；校验域名文件 multipart 请求体（@RequestParam MultipartFile file，无 consumes 限定）。
 * file：缺失/空 → 422「请选择上传文件」；扩展名须 txt（大小写不敏感，否则 422「上传文件只支持 txt 格式」）；>5000 字节 → 422「上传文件过大」；
 * 文件名须匹配 ^[a-zA-Z0-9_]{10,50}\.txt$（否则 422「不允许的文件名」）；UTF-8 读取失败 → 422「读取上传文件失败」。
 * 副作用：按文件名（去 .txt 的 stem）全局唯一 upsert work_wechat_verify_domain_file（他企已占用 → 422「验证文件名已被占用」）；内容原样入库供域名校验文件下载。
 */
@Schema(name = "WorkWechatDomainVerifyBody")
public class WorkWechatDomainVerifyBodyDoc {

	@Schema(description = "企微域名校验 txt 文件（文件名 [a-zA-Z0-9_]{10,50}.txt；≤5000 字节）", requiredMode = Schema.RequiredMode.REQUIRED, type = "string", format = "binary")
	public String file;
}
