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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；报名提交**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（i18n messages_zh_CN.properties，按校验顺序）：
 * <ul>
 *   <li>**只有会员才可以参与报名** —— claims 无有效 user_id（**本入口是嵌入 422，不是 401**，
 *       与 joinActivity 的真实 401 不同）</li>
 *   <li>**请指定报名活动** —— activity_id 合并后为 0</li>
 *   <li>**活动太火爆了，请稍后再试** —— Redis 抢锁 registrationSubmit:{userId}（3s）失败、
 *       genRecordNo:{activityId}:{groupNo}（10s）抢锁失败、或 INSERT 影响 0 行</li>
 *   <li>**活动不存在** / **活动未开始或已结束** / **仅限特定会员参加** / **仅限特定店铺参加** /
 *       **活动名额已满，下次请早哦**（仅 record_id=0 且 join_limit&gt;0 时按活动全量记录数判定）</li>
 *   <li>**只能修改自己的报名信息** / **当前报名状态不能修改** —— record_id&gt;0 分支</li>
 *   <li>**不能重复报名** —— record_id=0 且活动 is_allow_duplicate≠1 且已有同活动记录</li>
 *   <li>**报名数据不能为空** / **报名数据格式错误** —— formdata.content 缺失/空白/非数组/元素非对象/
 *       卡片 formdata 非数组/序列化失败</li>
 *   <li>**{字段}必填** / **{卡片}下的{字段}必填** —— is_required 为字符串 "true" 且答案为空
 *       （null/false/空串/"0"/0/空集合视为空）；卡片 title 非空时用带卡片文案</li>
 *   <li>**请填写正确的手机号** —— field_name=mobile 的答案非空且不匹配中国手机号</li>
 *   <li>**活动分组编码错误：{分组编码}** —— 活动 group_no 有效但该公司下查不到同分组活动</li>
 *   <li>**未查询到更新数据** —— 修改分支查无记录或 UPDATE 影响 0 行、积分回写影响 0 行</li>
 * </ul>
 *
 * <p>积分发放/白名单申请内部异常会以**原始异常 message** 抛出（非固定文案），同为本 422 形态。
 */
@Schema(
		name = "SelfserviceFrontRegistrationSubmitBizFailEnvelope",
		description = "报名提交业务失败信封（HTTP 200，data.status_code=422）")
public class SelfserviceFrontRegistrationSubmitBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SelfserviceFrontRegistrationSubmitBizFailDataDoc data;

	@Schema(name = "SelfserviceFrontRegistrationSubmitBizFailData")
	public static class SelfserviceFrontRegistrationSubmitBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "姓名必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}