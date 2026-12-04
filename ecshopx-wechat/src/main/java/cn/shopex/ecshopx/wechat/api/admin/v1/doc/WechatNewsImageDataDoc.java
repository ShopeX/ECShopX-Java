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
 * 仅 OpenAPI 文档；上传图文内图片成功 data（微信 uploadimg 响应剔除 errcode/errmsg 透传；**url 必须非空白 String** 否则 422「微信接口调用失败」）。
 */
@Schema(name = "WechatNewsImageData")
public class WechatNewsImageDataDoc {

	@Schema(description = "图片 URL（微信返回，已证键；用于图文正文）", example = "https://mmbiz.qpic.cn/mmbiz_jpg/demo/0?wx_fmt=jpeg")
	public String url;
}
