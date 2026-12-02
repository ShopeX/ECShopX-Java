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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量打标签成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * WechatFansTagsController.batchSetUserTags:717/724）。data 恒 1 键 status（布尔，固定 true）。
 * 证据：{@code WechatFansTagsBatchSetService.batchSetUserTags}（:70-91，@Transactional）——
 * appid 空 → 嵌入 400；openIds 空 → 嵌入 411；单用户：微信 diff untag/tag + DELETE binds + UPDATE wechat_fans.tagids（0 行 → 422「满足条件的用户不存在」）；
 * 多用户：逐 tag 微信 tagUsers + subscribed=true 粉丝合并 old+new 标签重建 binds + UPDATE tagids。
 * 控制器短路：单 openId 且三元组无粉丝行 → 直接 {status:true}。
 * @Activated(routeAlias="wxTags.batchSet")。
 */
@Schema(name = "WechatFansTagsBatchSetSuccessEnvelope")
public class WechatFansTagsBatchSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "打标签结果（恒 1 键）")
	public WechatFansTagsBatchSetDataDoc data;

	@Schema(name = "WechatFansTagsBatchSetData")
	public static class WechatFansTagsBatchSetDataDoc {

		@Schema(description = "固定布尔 true（含单用户粉丝不存在短路）", example = "true")
		public Boolean status;
	}
}