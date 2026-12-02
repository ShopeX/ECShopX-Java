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
 * 仅 OpenAPI 文档；删除微信标签成功信封（**标准 ApiResult**，{@code ApiResult.ok({tag_id})}，
 * WechatFansTagsController.wxtagDelete:265-282）。data 恒 1 键 tag_id（long 回显）。
 * 证据：{@code WechatFansTagsDeleteService.wxtagDelete}（:55-87）——先调微信 API deleteTag（第三方写；
 * appid 空/WxErrorException → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」；解析失败 → 422「微信接口返回无法解析」；
 * errcode≠0 → 422 errmsg 或「微信删除标签失败」）；TransactionTemplate 内本地行查无 → 422「tag_id={id}的微信标签不存在」；
 * delete ≤0/异常 → 422「删除标签失败」；DELETE wechat_tags + wechatfans_bind_wechattag。
 * 控制器：query tag_id 经 LeadingNumberParser，0/1/2 → 嵌入 411「不能修改0/1/2这三个系统默认保留的标签」；
 * company_id null/非数字/≤0 → 嵌入 411「company_id不能为空！」。
 * @Activated(routeAlias="wxTags.delete")。
 */
@Schema(name = "WechatFansTagsDeleteSuccessEnvelope")
public class WechatFansTagsDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public WechatFansTagsDeleteDataDoc data;

	@Schema(name = "WechatFansTagsDeleteData")
	public static class WechatFansTagsDeleteDataDoc {

		@Schema(description = "已删除的微信标签 ID（long 回显）", example = "100")
		public Long tag_id;
	}
}