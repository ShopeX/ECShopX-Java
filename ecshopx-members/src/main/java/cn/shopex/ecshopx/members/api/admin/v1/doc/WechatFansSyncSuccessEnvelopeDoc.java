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
 * 仅 OpenAPI 文档；同步粉丝成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * WechatFansController.syncWechatFans:548-568）。data 恒 1 键 status（布尔，固定 true）。
 * 证据：{@code WechatFansSyncService.syncWechatFans}（:56-98）——Redis 日限频（≥3 次 → 422「一天只能同步三次粉丝」；
 * 10 分钟内重复 → 422「十分钟内只能同步一次」）；appid 空 → 400「当前账号未绑定公众号或小程序，请先授权绑定」；
 * 微信 API 分页拉取 open_id（每页 10000），每页 publish 异步 dispatch（粉丝持久化）。
 * 控制器：JWT company_id null → 400「登录上下文无效」。
 * 副作用：Redis 限频列表写（rightPush + 当日过期）+ 微信 API 读 + 异步 dispatch。@Activated(routeAlias="wxFans.sync")。
 */
@Schema(name = "WechatFansSyncSuccessEnvelope")
public class WechatFansSyncSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "同步触发结果（恒 1 键）")
	public WechatFansSyncDataDoc data;

	@Schema(name = "WechatFansSyncData")
	public static class WechatFansSyncDataDoc {

		@Schema(description = "同步触发状态（固定布尔 true；粉丝持久化异步进行）", example = "true")
		public Boolean status;
	}
}