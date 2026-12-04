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
 * 仅 OpenAPI 文档；图文详情 data（微信 get_material 响应**原样透传含 errcode/errmsg**，非固定契约）。
 * 已证消费键：down_url/description（视频列表回填读取）；news_item 等其余键微信定义透传，样例仅含已证键。
 * 三形态：命中 → 微信响应对象；响应空/非对象/errcode!=0/任何异常 → **[]（静默）**；**materialId 为 http(s)/ftp/www 开头 URL → {down_url:该URL}（不调微信）**。
 */
@Schema(name = "WechatNewsDetailData")
public class WechatNewsDetailDataDoc {

	@Schema(description = "下载 URL（已证键；URL 形态 id 直接回显；视频素材返回）", example = "https://api.weixin.qq.com/cgi-bin/material/get?demo")
	public String down_url;

	@Schema(description = "描述（已证键；视频素材返回）", example = "示例视频")
	public String description;
}
