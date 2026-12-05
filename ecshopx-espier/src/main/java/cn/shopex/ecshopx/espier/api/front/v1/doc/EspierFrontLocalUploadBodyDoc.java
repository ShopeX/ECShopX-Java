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

package cn.shopex.ecshopx.espier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 本地上传 multipart 请求（consumes multipart/form-data；方法签名仅 HttpServletRequest，mpr.getFile("images") 读取）。
 * **仅支持 local 存储驱动**（否则嵌入 400 本地上传仅支持本地存储配置）。校验（全嵌入 400，THROW_BAD_REQUEST 分支）：
 * filetype=file → 不支持的文件存储类型file；Content-Type 缺失/主类型不符/子类型白名单（image: jpeg/jpg/png/gif；videos: mp4）→ 不支持的图片存储类型{ct}；>50MB → 图片上传最大为50M；写入失败 → 422 上传失败。
 */
@Schema(name = "EspierFrontLocalUploadBody", description = "本地上传 multipart（images part + 2 form 字段）")
public class EspierFrontLocalUploadBodyDoc {

	@Schema(type = "string", format = "binary", description = "文件 part（名恒 images；缺 → 嵌入 400 请上传图片；image 盘 jpeg/jpg/png/gif ≤50MB）")
	public String images;

	@Schema(description = "存储类型（form 字段；缺省 image；白名单 image/videos，file → 400 不支持的文件存储类型file）", example = "image")
	public String filetype;

	@Schema(description = "分组（可选 form 字段；非空进对象键路径段）")
	public String group;
}
