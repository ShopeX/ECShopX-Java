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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；上传素材参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "WechatMaterialUploadBizFailData")
public class WechatMaterialUploadBizFailDataDoc {

	@Schema(description = "错误文案：当前账号未绑定公众号，请先绑定公众号 / 缺少上传文件（非 multipart 或 file 缺失/空）/ 素材类型不正确 / 微信公众平台「上传临时素材」接口仅接受 media 文件与 type 参数，不提供标题与简介字段；临时视频无法与永久素材 add_material 的 description JSON 对齐（临时+video）/ 上传素材失败（size≤0）/ 微信接口调用失败（token 空/IO/响应空/非法 JSON）/ {微信errmsg}（errcode!=0）/ {异常message}（RestClient/运行时）", example = "素材类型不正确")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
