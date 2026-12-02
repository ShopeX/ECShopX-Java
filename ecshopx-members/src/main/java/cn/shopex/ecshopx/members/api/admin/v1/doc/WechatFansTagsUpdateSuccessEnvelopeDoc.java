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
 * 仅 OpenAPI 文档；微信标签更新成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * WechatFansTagsController.wxtagUpdate:367-369）。data 恒 3 键：company_id / tag_id / tag_name。
 * 证据：{@code WechatFansTagsUpdateService.wxtagUpdate}（:46-86）——同公司同 appid 重名 → **嵌入 500「标签名称已存在，请重新输入」**；
 * 微信 API updateTag（第三方写；appid 空/WxErrorException → 嵌入 400；解析失败 → 422「微信接口返回无法解析」；errcode≠0 → 422 errmsg）；
 * 本地行查无 → 422「tag_id={id}的微信标签不存在」；updateById ≤0/异常 → 422「保存标签失败」。**无 @Transactional**。
 * 控制器：tag_id 无效 → 嵌入 411「标签Id必填」/ 非数字 → 嵌入 400「标签Id格式不正确」；tag_name 无效 → 嵌入 411「用户标签名必填」/ 超长 → 嵌入 411。
 * company_id 取 JWT **可 null**（readCompanyIdNullableFromJwt）。@Activated(routeAlias="wxTags.update")。
 */
@Schema(name = "WechatFansTagsUpdateSuccessEnvelope")
public class WechatFansTagsUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 3 键）")
	public WechatFansTagsUpdateDataDoc data;

	@Schema(name = "WechatFansTagsUpdateData")
	public static class WechatFansTagsUpdateDataDoc {

		@Schema(description = "公司 ID（库内行值）", example = "1")
		public Long company_id;

		@Schema(description = "微信标签 ID（入参回显）", example = "100")
		public Long tag_id;

		@Schema(description = "新标签名（入参回显）", example = "高价值")
		public String tag_name;
	}
}