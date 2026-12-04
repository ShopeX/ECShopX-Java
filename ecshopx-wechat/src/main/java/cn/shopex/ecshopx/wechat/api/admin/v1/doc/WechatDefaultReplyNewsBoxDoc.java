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
 * 仅 OpenAPI 文档；voice/news 类型 reply_content 包装（恒 2 键 {content,media_id}）。
 * content = PermanentMaterialClient.fetchPermanentMaterialForReply 结果（微信永久素材，形状随素材类型）。
 */
@Schema(name = "WechatDefaultReplyNewsBox")
public class WechatDefaultReplyNewsBoxDoc {

	@Schema(description = "永久素材内容（微信素材接口返回，形状随素材类型）", example = "{\"news_item\":[{\"title\":\"示例图文\",\"url\":\"https://mp.weixin.qq.com/s/demo\"}]}")
	public Object content;

	@Schema(description = "素材 media_id（原 reply_content 字符串）", example = "MEDIA_ID_DEMO")
	public String media_id;
}
