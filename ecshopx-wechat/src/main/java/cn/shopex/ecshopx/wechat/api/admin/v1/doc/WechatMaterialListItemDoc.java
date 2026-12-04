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
 * 仅 OpenAPI 文档；永久素材列表元素（微信 batchget_material item 元素**原样透传**，非固定契约）。
 * 已证键：media_id（video 分支读取）；**type=video 时每元素追加 url/desc**（逐素材调 get_material 取 down_url/description，缺失空串）。
 * 其余键（name/update_time/content 等）由微信返回透传，本仓库代码未读取；样例仅含已证键。
 */
@Schema(name = "WechatMaterialListItem")
public class WechatMaterialListItemDoc {

	@Schema(description = "素材 media_id（已证键；video 分支据此取详情）", example = "MEDIA_ID_DEMO")
	public String media_id;

	@Schema(description = "视频下载 URL（**条件键：type=video 才追加**；缺失空串）", example = "https://api.weixin.qq.com/cgi-bin/material/get?demo")
	public String url;

	@Schema(description = "视频描述（条件键同上；缺失空串）", example = "示例视频")
	public String desc;
}
