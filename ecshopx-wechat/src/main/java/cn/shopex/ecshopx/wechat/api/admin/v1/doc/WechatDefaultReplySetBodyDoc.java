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
 * 仅 OpenAPI 文档；设置默认回复请求体（@FlexibleBody(required=false) Map；resolveSubscribeReplyField：**body 键优先**，否则 query/表单参数 trim，均无 → null）。
 * reply_type/reply_content **无校验原样存**（任意类型含 null；查询侧按 text/image/voice/news 解释，其他类型读出 []）。
 * 副作用：Redis SET defaultReply:{sha1(appid+message_default_autoreply_info)}（{reply_type,reply_content} JSON，无 TTL）。
 */
@Schema(name = "WechatDefaultReplySetBody")
public class WechatDefaultReplySetBodyDoc {

	@Schema(description = "回复类型（无校验原样存；惯例 text/image/voice/news）", example = "text")
	public Object reply_type;

	@Schema(description = "回复内容（无校验原样存；text/image 文本，voice/news 素材 media_id）", example = "欢迎关注示例公众号！")
	public Object reply_content;
}
