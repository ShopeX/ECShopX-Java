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
 * 仅 OpenAPI 文档；微信标签创建成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * WechatFansTagsController.wxtagCreate:135-137）。data 恒 2 键：tag_id（微信返回 long）/ tag_name。
 * 证据：{@code WechatFansTagsCreateService.wxtagCreate}（:47-91）——同公司同 appid 标签名重复 → 422「标签名不能重复！」；
 * 微信 API createTag（第三方写；appid 空/WxErrorException → 嵌入 400；解析失败 → 422「微信接口返回无法解析」；errcode≠0 → 422 errmsg；
 * id 非 Number → 422「微信创建标签失败」）；INSERT wechat_tags ≤0/异常 → 422「保存标签失败」。**无 @Transactional**。
 * 控制器：tag_name 无效 → 嵌入 411「用户标签必填」；UTF-8 >30 字节 → 嵌入 411「标签名长度必须小于30个字符!」；
 * company_id null/非数字/≤0 → 嵌入 411「company_id不能为空！」。
 * @Activated(routeAlias="wxTags.create")。
 */
@Schema(name = "WechatFansTagsCreateSuccessEnvelope")
public class WechatFansTagsCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "创建结果（恒 2 键）")
	public WechatFansTagsCreateDataDoc data;

	@Schema(name = "WechatFansTagsCreateData")
	public static class WechatFansTagsCreateDataDoc {

		@Schema(description = "微信标签 ID（微信 API 返回）", example = "100")
		public Long tag_id;

		@Schema(description = "标签名（微信返回 name，缺省入参）", example = "高价值")
		public String tag_name;
	}
}