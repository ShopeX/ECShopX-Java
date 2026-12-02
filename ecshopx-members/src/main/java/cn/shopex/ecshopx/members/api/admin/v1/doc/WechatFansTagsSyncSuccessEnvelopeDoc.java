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
 * 仅 OpenAPI 文档；同步标签成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", Boolean.TRUE))}，
 * WechatFansTagsController.syncWechatTags:674-676）。data 恒 1 键 status（布尔，固定 true）。
 * 证据：副作用同步执行——{@code SyncWechatTagsDispatchPublisherImpl.publish}（eventDefaults=DispatchMode.SYNC）
 * → {@code SyncWechatTagsDispatchListener.onEvent} → {@code WechatFansTagsSyncService.syncWechatTags}：
 * 微信 tags/get 拉取标签（第三方读）+ TransactionTemplate 内 wechat_tags upsert / 远端已删的本地标签 DELETE。
 * 监听器异常原样上抛（HTTP 仍 200，Dingo 失败信封）：400 未绑定 / 422 微信接口返回无法解析・微信获取标签失败・
 * 待删除的微信标签不存在・保存标签失败・微信 errmsg。
 * @Activated(routeAlias="wxTags.sync")。
 */
@Schema(name = "WechatFansTagsSyncSuccessEnvelope")
public class WechatFansTagsSyncSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "同步结果（恒 1 键）")
	public WechatFansTagsSyncDataDoc data;

	@Schema(name = "WechatFansTagsSyncData")
	public static class WechatFansTagsSyncDataDoc {

		@Schema(description = "固定布尔 true（同步完成后返回）", example = "true")
		public Boolean status;
	}
}