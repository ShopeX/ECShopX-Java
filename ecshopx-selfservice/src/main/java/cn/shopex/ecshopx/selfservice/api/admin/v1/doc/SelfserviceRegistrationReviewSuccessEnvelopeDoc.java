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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；报名审核成功信封（标准 ApiResult）。
 * 副作用（**方法无 @Transactional**）：Redis 防重锁 registrationReview:{record_id}（setIfAbsent 3s，失败 → 422「操作太频繁，请稍后再试」）；
 * UPDATE 记录 status/reason/updated + reason 多语言表 UPSERT；**通过分支**：活动缺失 → 422「未查询到更新数据」，
 * 否则 activitySuccess（gift_points>0 且未发放 → 会员加积分并回写 get_points；is_white_list=1 且 enterprise_ids 非空且未加白 → 企业白名单应用；
 * 内部异常转 ResourceException 422 原文案）；通知 sendMassage（is_sms_notice → 场景短信 registration_success_notice/registration_fail_notice 发至表单手机号；
 * is_wxapp_notice → 微信小程序模板消息；**通知失败仅记日志不影响响应**）。PUT 触发 @ShopLog。
 * @Activated(routeAlias="selfhelp.registrationRecord.review")。
 */
@Schema(name = "SelfserviceRegistrationReviewSuccessEnvelope")
public class SelfserviceRegistrationReviewSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键 status=记录行）")
	public SelfserviceRegistrationReviewSuccessDataDoc data;
}
