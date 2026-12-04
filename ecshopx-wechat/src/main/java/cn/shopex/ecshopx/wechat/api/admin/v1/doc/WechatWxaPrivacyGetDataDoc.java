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
 * 仅 OpenAPI 文档；隐私指引查询成功 data（微信 OPEN_GET_PRIVACY_SETTING 响应 JSON 整体 convertValue 透传，键名由微信接口决定）。
 * 固定可证键：owner_setting（本服务读取并转换 store_expire_timestamp）、setting_list（同族 SET 端点向微信提交的同名键；元素结构微信定义，仓库无处理代码）、
 * errcode/errmsg（微信接口族响应信封键，证据：WxaSetPrivacySettingService 读取同族 OPEN_SET_PRIVACY_SETTING 响应）。其余键原样透传，不在此枚举。
 * 本 GET 不检查 errcode（非 0 也原样返回，与 SET 不同）。
 */
@Schema(name = "WechatWxaPrivacyGetData")
public class WechatWxaPrivacyGetDataDoc {

	@Schema(description = "微信业务码（透传，0 成功；本 GET 不校验非 0）", example = "0")
	public Integer errcode;

	@Schema(description = "微信提示文案（透传）", example = "ok")
	public String errmsg;

	@Schema(description = "隐私收集方设置（微信对象透传；store_expire_timestamp 有转换）")
	public WechatWxaPrivacyGetOwnerSettingDoc owner_setting;

	@Schema(description = "隐私收集项列表（微信原样透传；元素结构由微信 getprivacysetting 定义，仓库无元素键处理代码）", example = "[]")
	public java.util.List<Object> setting_list;
}
