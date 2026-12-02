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
 * 仅 OpenAPI 文档；修改备注成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * WechatFansController.wxremark:384-386）。data 为更新后粉丝行（恒 18 键，**复用 WechatFansInfoRow**）。
 * 证据：{@code WechatFansRemarkService.wxremark}（:43-71）——先调微信公众号 API updateRemark（第三方写；
 * appid 空/WxErrorException → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」；errcode≠0/解析失败 → 真实 500）；
 * 本地行查无/update 0 行 → 422「满足条件的用户不存在」；UPDATE wechat_fans（remark+updated）。**无 @Transactional**。
 * 控制器校验：open_id 无效 → 嵌入 411「用户标识必填」；remark UTF-8 >30 字节 → 嵌入 411「备注长度必须小于30个字符!」。
 * @Activated(routeAlias="wxFans.remark")。
 */
@Schema(name = "WechatFansRemarkSuccessEnvelope")
public class WechatFansRemarkSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后粉丝行（恒 18 键，remark/updated 已刷新）")
	public WechatFansInfoRowDoc data;
}