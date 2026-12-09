import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
interface Session {accessToken:string;userId:string;role:string;branch:string;}
interface Payment {reference:string;accountNumber:string;amount:number;channel:string;operation:string;status:string;fraudScore:number;fraudReasons:string;maker:string;}
@Component({selector:'app-root',standalone:true,imports:[CommonModule,FormsModule],templateUrl:'./app.component.html'})
export class AppComponent {
  session:Session|null=null; username='teller'; password=''; message=''; busy=false;
  accounts:any[]=[];customers:any[]=[];cards:any[]=[];payments:Payment[]=[];detail:any=null;
  operation='DEPOSIT'; reference=''; accountNumber='ACC1001'; targetAccount='ACC1002'; amount=1000;
  customerId='';fullName='';accountId='';accountCustomer='';accountType='SAVINGS';verifyId='';
  cardId='';cardAccount='ACC1001';cardType='DEBIT';creditLimit=0;
  private core='http://127.0.0.1:8180/api';
  constructor(private http:HttpClient){}
  get canWrite(){return ['TELLER','MANAGER'].includes(this.session?.role||'');}
  get canReadAccounts(){return ['TELLER','MANAGER','AUDITOR'].includes(this.session?.role||'');}
  private headers(){return new HttpHeaders({Authorization:`Bearer ${this.session?.accessToken}`});}
  private async get<T>(path:string){return firstValueFrom(this.http.get<T>(this.core+path,{headers:this.headers()}));}
  private async post<T>(path:string,body:unknown){return firstValueFrom(this.http.post<T>(this.core+path,body,{headers:this.headers()}));}
  async run(action:()=>Promise<void>){if(this.busy)return;this.busy=true;this.message='';try{await action();}catch(e:any){this.message=e?.error?.error||e?.message||'Request failed';if(e?.status===401&&this.session)this.logout();}finally{this.busy=false;}}
  login(){return this.run(async()=>{this.session=await firstValueFrom(this.http.post<Session>('http://127.0.0.1:8180/api/auth/login',{username:this.username,password:this.password}));this.password='';await this.refresh();});}
  logout(){this.session=null;this.accounts=[];this.customers=[];this.cards=[];this.payments=[];this.detail=null;this.password='';}
  async refresh(){this.payments=await this.get<Payment[]>('/transactions');if(this.canReadAccounts){[this.accounts,this.customers,this.cards]=await Promise.all([this.get<any[]>('/accounts'),this.get<any[]>('/customers'),this.get<any[]>('/cards')]);}}
  refreshClick(){return this.run(()=>this.refresh());}
  submit(){return this.run(async()=>{const ref=this.reference.trim()||'BR-'+crypto.randomUUID();this.reference=ref;const body={reference:ref,accountNumber:this.accountNumber,targetAccount:this.operation==='TRANSFER'?this.targetAccount:null,cardId:null,amount:this.amount,channel:'BRANCH',operation:this.operation,newBeneficiary:false,unusualLocation:false,recognizedDevice:true};const path=this.operation==='DEPOSIT'?'/deposits':this.operation==='WITHDRAWAL'?'/withdrawals':'/transactions';const payload=this.operation==='TRANSFER'?body:{reference:ref,accountNumber:this.accountNumber,amount:this.amount};const p=await this.post<Payment>(path,payload);this.message=`${p.reference}: ${p.status}`;this.detail=p;await this.refresh();});}
  newReference(){this.reference='';}
  createCustomer(){return this.run(async()=>{this.detail=await this.post('/customers',{id:this.customerId,fullName:this.fullName});await this.refresh();});}
  verify(){return this.run(async()=>{this.detail=await this.post('/kyc/'+encodeURIComponent(this.verifyId)+'/verify',{});await this.refresh();});}
  createAccount(){return this.run(async()=>{this.detail=await this.post('/accounts',{id:this.accountId,customerId:this.accountCustomer,type:this.accountType});await this.refresh();});}
  createCard(){return this.run(async()=>{this.detail=await this.post('/cards',{id:this.cardId,accountNumber:this.cardAccount,type:this.cardType,creditLimit:this.cardType==='DEBIT'?0:this.creditLimit});await this.refresh();});}
  decide(p:Payment,approve:boolean){return this.run(async()=>{const route=this.session?.role==='FRAUD_ANALYST'?'fraud-review':'approval';this.detail=await this.post('/transactions/'+encodeURIComponent(p.reference)+'/'+route,{approve});await this.refresh();});}
  ledger(p:Payment){return this.run(async()=>{this.detail=await this.get('/ledger/'+encodeURIComponent(p.reference));});}
  notifications(){return this.run(async()=>{this.detail=await this.get('/notifications');});}
  audit(){return this.run(async()=>{this.detail=await this.get('/audit');});}
  val(row:any,key:string){return row[key]??row[key.toUpperCase()];}
}
